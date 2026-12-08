package com.ufpso.sentir.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ufpso.sentir.datos.Criterios
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ufpso.sentir.ui.viewmodel.CriteriosViewModel
import com.ufpso.sentir.ui.tema.*

// ------------------------------------------------------------
// Gravedad
// ------------------------------------------------------------

fun colorTexto(gravedad: String) = when (gravedad) {
    "punto" -> Indigo      // el punto donde se reportó la emergencia
    "alta" -> RojoAlta
    "media" -> NaranjaMedia
    else -> VerdeBaja
}

fun colorFondo(gravedad: String) = when (gravedad) {
    "alta" -> FondoAlta
    "media" -> FondoMedia
    else -> FondoBaja
}

fun iconoGravedad(gravedad: String): ImageVector = when (gravedad) {
    "alta" -> Icons.Filled.Warning
    "media" -> Icons.Filled.Error
    else -> Icons.Filled.CheckCircle
}

// La gravedad siempre va con ícono y texto, no solo color
@Composable
fun ChipGravedad(gravedad: String, onInfo: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colorFondo(gravedad))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(iconoGravedad(gravedad), contentDescription = null, tint = colorTexto(gravedad), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Gravedad $gravedad", color = colorTexto(gravedad), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        if (onInfo != null) {
            TextButton(onClick = onInfo, contentPadding = PaddingValues(horizontal = 6.dp)) {
                Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("¿Qué significa?", fontSize = 13.sp)
            }
        }
    }
}

// Tarjeta con la explicación de por qué tiene esa gravedad
@Composable
fun TarjetaMotivos(gravedad: String, motivos: List<String>) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text("¿Por qué la gravedad es $gravedad?", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            motivos.forEach { motivo ->
                Row(Modifier.padding(vertical = 2.dp)) {
                    Text("•  ", color = colorTexto(gravedad), fontWeight = FontWeight.Bold)
                    Text(motivo)
                }
            }
        }
    }
}

// Hoja inferior que explica cómo se calcula la gravedad (los datos vienen de la API)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojaGravedad(onCerrar: () -> Unit) {
    val vm: CriteriosViewModel = viewModel()
    val datos = vm.estado

    ModalBottomSheet(onDismissRequest = onCerrar) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
            Text("¿Cómo se calcula la gravedad?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            when (val d = datos) {
                is Estado.Cargando -> CircularProgressIndicator()
                is Estado.Error -> Text(d.mensaje)
                is Estado.Listo<Criterios> -> {
                    // Cada criterio es un bloque con sus tres niveles uno debajo del otro,
                    // así el texto no se corta en pantallas angostas
                    d.datos.criterios.forEach { c ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Text(c.nombre, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            NivelCriterio("alta", c.alta)
                            NivelCriterio("media", c.media)
                            NivelCriterio("baja", c.baja)
                        }
                        HorizontalDivider()
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(d.datos.regla, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onCerrar, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Entendido") }
        }
    }
}

// Una línea del criterio: etiqueta de color + texto. Ej: "Alta  Más de 100"
@Composable
private fun NivelCriterio(gravedad: String, texto: String) {
    Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            gravedad.replaceFirstChar { it.uppercase() },
            color = colorTexto(gravedad),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colorFondo(gravedad))
                .padding(horizontal = 10.dp, vertical = 2.dp)
                .width(52.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(texto, fontSize = 14.sp)
    }
}

@Composable
fun Leyenda() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf("alta", "media", "baja").forEach { g ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(colorTexto(g)))
                Spacer(Modifier.width(4.dp))
                Text("Gravedad $g", fontSize = 12.sp)
            }
        }
    }
}

// ------------------------------------------------------------
// Otros componentes
// ------------------------------------------------------------

fun iconoTipo(tipo: String): ImageVector = when (tipo) {
    "huracan" -> Icons.Filled.Air
    "inundacion" -> Icons.Filled.WaterDrop
    "deslizamiento" -> Icons.Filled.Terrain
    "incendio" -> Icons.Filled.LocalFireDepartment
    "sismo" -> Icons.Filled.Waves
    else -> Icons.Filled.Warning
}

@Composable
fun IconoCirculo(icono: ImageVector, color: Color = MaterialTheme.colorScheme.primary) {
    Box(
        modifier = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = color)
    }
}

@Composable
fun TextoAyuda(texto: String) {
    Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(titulo: String, subtitulo: String? = null, onAtras: (() -> Unit)? = null) {
    TopAppBar(
        title = {
            Column {
                Text(titulo, fontWeight = FontWeight.SemiBold)
                if (subtitulo != null) Text(subtitulo, fontSize = 13.sp)
            }
        },
        navigationIcon = {
            if (onAtras != null) {
                TextButton(onClick = onAtras) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text("Atrás", color = Color.White)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White
        )
    )
}

// Barra de abajo: Inicio, Emergencias, Mapa y Reportes
@Composable
fun BarraInferior(nav: NavController, seleccion: String) {
    val opciones = listOf(
        Triple("inicio", "Inicio", Icons.Filled.Home),
        Triple("emergencias", "Emergencias", Icons.AutoMirrored.Filled.List),
        Triple("mapa", "Mapa", Icons.Filled.Map),
        Triple("reporte", "Reportes", Icons.Filled.Description)
    )
    NavigationBar(containerColor = Color.White) {
        opciones.forEach { (ruta, texto, icono) ->
            NavigationBarItem(
                selected = seleccion == ruta,
                onClick = {
                    if (seleccion != ruta) {
                        nav.navigate(ruta) {
                            popUpTo("inicio")
                            launchSingleTop = true
                        }
                    }
                },
                icon = { Icon(icono, contentDescription = null) },
                label = { Text(texto) }
            )
        }
    }
}
