package com.ufpso.sentir.ui.componentes

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.ufpso.sentir.R
import com.ufpso.sentir.datos.ZonaItem
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

// Centro de Ocaña, por si no hay zonas
val OCANA = GeoPoint(8.2378, -73.3561)

// Mapa con OpenStreetMap (osmdroid). No necesita API key como Google Maps.
// Cada zona es un marcador del color de su gravedad.
@Composable
fun MapaZonas(
    zonas: List<ZonaItem>,
    modifier: Modifier = Modifier,
    zoom: Double = 14.0,
    interactivo: Boolean = true,   // el mapa pequeño del panorama no se mueve, así no pelea con el scroll
    onZonaClick: (ZonaItem) -> Unit = {}
) {
    val context = LocalContext.current

    val mapa = remember {
        // osmdroid pide identificar la app antes de crear el mapa
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(zoom)
            controller.setCenter(OCANA)
            if (!interactivo) setOnTouchListener { _, _ -> true }
        }
    }

    DisposableEffect(Unit) {
        mapa.onResume()
        onDispose {
            mapa.onPause()
            mapa.onDetach()
        }
    }

    // cuando llegan zonas nuevas se centra el mapa en ellas
    LaunchedEffect(zonas) {
        if (zonas.isNotEmpty()) {
            val lat = zonas.map { it.latitud }.average()
            val lon = zonas.map { it.longitud }.average()
            mapa.controller.setCenter(GeoPoint(lat, lon))
        }
    }

    AndroidView(
        factory = { mapa },
        modifier = modifier,
        update = { vista ->
            vista.overlays.clear()
            zonas.forEach { zona ->
                val marcador = Marker(vista)
                marcador.position = GeoPoint(zona.latitud, zona.longitud)
                marcador.title = zona.nombre
                marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marcador.icon = ContextCompat.getDrawable(context, R.drawable.ic_marcador)?.mutate()?.apply {
                    setTint(colorTexto(zona.gravedad).toArgb())
                }
                marcador.setOnMarkerClickListener { _, _ ->
                    onZonaClick(zona)
                    true
                }
                vista.overlays.add(marcador)
            }
            vista.invalidate()
        }
    )
}

// Mapa para ELEGIR un punto: la persona toca el mapa y queda el marcador ahí.
// Se usa en "Registrar emergencia".
@Composable
fun MapaElegirPunto(
    latitud: Double?,
    longitud: Double?,
    onElegir: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val alElegir by rememberUpdatedState(onElegir)

    val mapa = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(14.5)
            controller.setCenter(OCANA)
        }
    }

    // capa que escucha los toques sobre el mapa
    val toques = remember {
        MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                alElegir(p.latitude, p.longitude)
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        })
    }

    DisposableEffect(Unit) {
        mapa.onResume()
        onDispose {
            mapa.onPause()
            mapa.onDetach()
        }
    }

    AndroidView(
        factory = { mapa },
        modifier = modifier,
        update = { vista ->
            vista.overlays.clear()
            vista.overlays.add(toques)
            if (latitud != null && longitud != null) {
                val marcador = Marker(vista)
                marcador.position = GeoPoint(latitud, longitud)
                marcador.title = "Ubicación de la emergencia"
                marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marcador.icon = ContextCompat.getDrawable(context, R.drawable.ic_marcador)
                vista.overlays.add(marcador)
            }
            vista.invalidate()
        }
    )
}
