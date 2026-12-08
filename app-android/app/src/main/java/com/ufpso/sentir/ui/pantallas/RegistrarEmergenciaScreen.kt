package com.ufpso.sentir.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ufpso.sentir.ui.componentes.*
import com.ufpso.sentir.ui.viewmodel.RegistrarEmergenciaViewModel
import com.ufpso.sentir.ui.viewmodel.TIPOS_EMERGENCIA
import java.util.Locale

// Formulario para registrar una emergencia nueva (POST /emergencias)
@Composable
fun RegistrarEmergenciaScreen(nav: NavController) {
    val vm: RegistrarEmergenciaViewModel = viewModel()
    var abrirTipos by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BarraSuperior("Registrar emergencia", onAtras = { nav.popBackStack() }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextoAyuda("Llena los datos de la emergencia. Los campos con * son obligatorios.")

            OutlinedTextField(
                value = vm.nombre,
                onValueChange = { vm.nombre = it },
                label = { Text("Nombre de la emergencia *") },
                placeholder = { Text("Ej: Inundación barrio El Carmen") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Tipo de emergencia
            Text("Tipo de emergencia *", fontWeight = FontWeight.SemiBold)
            Box {
                OutlinedButton(
                    onClick = { abrirTipos = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(iconoTipo(vm.tipo.first), contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(vm.tipo.second, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Abrir tipos")
                }
                DropdownMenu(expanded = abrirTipos, onDismissRequest = { abrirTipos = false }) {
                    TIPOS_EMERGENCIA.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion.second) },
                            leadingIcon = { Icon(iconoTipo(opcion.first), contentDescription = null) },
                            onClick = {
                                vm.tipo = opcion
                                abrirTipos = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = vm.descripcion,
                onValueChange = { vm.descripcion = it },
                label = { Text("¿Qué está pasando?") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // Ubicación
            Text("Ubicación *", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = vm.direccion,
                onValueChange = { vm.direccion = it },
                label = { Text("Barrio, vereda o punto de referencia *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.municipio,
                onValueChange = { vm.municipio = it },
                label = { Text("Municipio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextoAyuda("Toca el mapa en el lugar exacto de la emergencia")
            MapaElegirPunto(
                latitud = vm.latitud,
                longitud = vm.longitud,
                onElegir = { lat, lon -> vm.elegirUbicacion(lat, lon) },
                modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp))
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                val lat = vm.latitud
                val lon = vm.longitud
                Text(
                    if (lat != null && lon != null)
                        "Punto elegido: ${String.format(Locale.US, "%.5f", lat)}, ${String.format(Locale.US, "%.5f", lon)}"
                    else "Todavía no has elegido el punto en el mapa",
                    fontSize = 13.sp
                )
            }

            // Personas (opcional, ayuda a calcular la gravedad)
            Text("Personas (si ya se sabe)", fontWeight = FontWeight.SemiBold)
            TextoAyuda("Con estos números el sistema calcula la gravedad. Si no se sabe, déjalos vacíos.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoNumero("Afectadas", vm.personas, { vm.personas = it }, Modifier.weight(1f))
                CampoNumero("Heridas", vm.heridos, { vm.heridos = it }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoNumero("Desaparecidas", vm.desaparecidos, { vm.desaparecidos = it }, Modifier.weight(1f))
                CampoNumero("Fallecidas", vm.fallecidos, { vm.fallecidos = it }, Modifier.weight(1f))
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    vm.registrar { idNueva ->
                        // al guardar, mostramos la ubicación de la emergencia nueva
                        nav.navigate("ubicacion/$idNueva?nueva=true") {
                            popUpTo("registrar") { inclusive = true }
                        }
                    }
                },
                enabled = !vm.guardando,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (vm.guardando) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar emergencia", fontSize = 16.sp)
                }
            }
        }
    }
}

// Campo que solo deja escribir números
@Composable
private fun CampoNumero(etiqueta: String, valor: String, onCambio: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = valor,
        onValueChange = { nuevo -> onCambio(nuevo.filter { it.isDigit() }.take(6)) },
        label = { Text(etiqueta) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}
