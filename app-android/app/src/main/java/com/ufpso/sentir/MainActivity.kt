package com.ufpso.sentir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ufpso.sentir.ui.pantallas.*
import com.ufpso.sentir.ui.tema.SentirTema

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SentirTema {
                Navegacion()
            }
        }
    }
}

// Todas las pantallas de la app y cómo se llega a cada una
@Composable
fun Navegacion() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "login") {

        composable("login") {
            LoginScreen(onIngresar = {
                nav.navigate("inicio") {
                    popUpTo("login") { inclusive = true }  // para que "atrás" no vuelva al login
                }
            })
        }

        composable("inicio") { InicioScreen(nav) }

        composable("emergencias") { EmergenciasScreen(nav) }

        composable(
            "panorama/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            PanoramaScreen(nav, it.arguments?.getInt("id") ?: 0)
        }

        // emergenciaId = 0 -> mapa con todas las emergencias
        composable(
            "mapa?emergenciaId={emergenciaId}",
            arguments = listOf(navArgument("emergenciaId") { type = NavType.IntType; defaultValue = 0 })
        ) {
            MapaScreen(nav, it.arguments?.getInt("emergenciaId") ?: 0)
        }

        composable(
            "zonas/{emergenciaId}",
            arguments = listOf(navArgument("emergenciaId") { type = NavType.IntType })
        ) {
            ZonasScreen(nav, it.arguments?.getInt("emergenciaId") ?: 0)
        }

        composable(
            "zona/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            DetalleZonaScreen(nav, it.arguments?.getInt("id") ?: 0)
        }

        // tab = 0 nuevo reporte, tab = 1 reportes anteriores
        composable(
            "reporte?emergenciaId={emergenciaId}&tab={tab}",
            arguments = listOf(
                navArgument("emergenciaId") { type = NavType.IntType; defaultValue = 0 },
                navArgument("tab") { type = NavType.IntType; defaultValue = 0 }
            )
        ) {
            ReporteScreen(
                nav,
                emergenciaId = it.arguments?.getInt("emergenciaId") ?: 0,
                pestanaInicial = it.arguments?.getInt("tab") ?: 0
            )
        }

        composable("generado") { ReporteGeneradoScreen(nav) }

        // POST /emergencias
        composable("registrar") { RegistrarEmergenciaScreen(nav) }

        // GET /emergencias/{id}/ubicacion   (nueva = true cuando se acaba de registrar)
        composable(
            "ubicacion/{id}?nueva={nueva}",
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("nueva") { type = NavType.BoolType; defaultValue = false }
            )
        ) {
            UbicacionScreen(
                nav,
                emergenciaId = it.arguments?.getInt("id") ?: 0,
                recienRegistrada = it.arguments?.getBoolean("nueva") ?: false
            )
        }
    }
}
