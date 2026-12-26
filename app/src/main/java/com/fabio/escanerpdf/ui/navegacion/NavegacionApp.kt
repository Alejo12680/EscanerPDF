package com.fabio.escanerpdf.ui.navegacion

import android.os.Process
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fabio.escanerpdf.ui.bienvenida.PantallaBienvenida
import com.fabio.escanerpdf.ui.camara.PantallaCamara
import com.fabio.escanerpdf.ui.filtros.PantallaFiltros
import com.fabio.escanerpdf.ui.inicio.PantallaInicio
import com.fabio.escanerpdf.ui.recorte.PantallaRecorte
import com.fabio.escanerpdf.ui.revision.PantallaRevision
import com.fabio.escanerpdf.viewmodel.EscanerViewModel

private object Rutas {
    const val BIENVENIDA = "bienvenida"
    const val INICIO = "inicio"
    const val CAMARA = "camara"
    const val RECORTE = "recorte"
    const val FILTROS = "filtros"
    const val REVISION = "revision"
}

@Composable
fun NavegacionApp() {
    val navController = rememberNavController()
    val contexto = LocalContext.current
    val actividad = LocalActivity.current

    val escaner: EscanerViewModel = viewModel()

    val error = escaner.mensajeError
    LaunchedEffect(error) {
        if (error != null) {
            Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
            escaner.mensajeErrorMostrado()
        }
    }

    fun irARevision() {
        navController.navigate(Rutas.REVISION) {
            popUpTo(Rutas.INICIO)
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = Rutas.BIENVENIDA) {
        composable(Rutas.BIENVENIDA) {
            PantallaBienvenida(
                alTerminar = {
                    navController.navigate(Rutas.INICIO) {
                        popUpTo(Rutas.BIENVENIDA) { inclusive = true }
                    }
                },
            )
        }
        composable(Rutas.INICIO) {
            PantallaInicio(
                pdfResaltado = escaner.pdfRecienCreado,
                alCerrarApp = {
                    actividad?.finishAndRemoveTask()
                    Process.killProcess(Process.myPid())
                },
                alEscanear = { carpeta ->
                    escaner.nuevoDocumento(carpeta)
                    navController.navigate(Rutas.CAMARA)
                },
            )
        }
        composable(Rutas.CAMARA) {
            PantallaCamara(
                cantidadPaginas = escaner.paginas.size,
                importando = escaner.ocupado,
                alCapturar = { foto, hojaEnVivo ->
                    escaner.cargarFoto(foto, hojaEnVivo)
                    navController.navigate(Rutas.RECORTE)
                },
                alImportar = { fotos ->
                    escaner.importarFotos(fotos) { navController.navigate(Rutas.RECORTE) }
                },
                alIrARevision = { irARevision() },
                alVolver = {
                    if (escaner.paginas.isEmpty()) navController.popBackStack() else irARevision()
                },
            )
        }
        composable(Rutas.RECORTE) {
            PantallaRecorte(
                escaner = escaner,
                alRepetir = {
                    escaner.descartarFoto()
                    navController.popBackStack()
                },
                alVolverACamara = { navController.popBackStack() },
                alSiguiente = {
                    escaner.prepararFiltros()
                    navController.navigate(Rutas.FILTROS) { launchSingleTop = true }
                },
            )
        }
        composable(Rutas.FILTROS) {
            PantallaFiltros(
                escaner = escaner,
                alVolver = {
                    escaner.volverAlRecorte()
                    navController.popBackStack()
                },
                alOtraPagina = { navController.popBackStack(Rutas.CAMARA, inclusive = false) },
                alTerminar = { irARevision() },
                alSiguienteFoto = { navController.popBackStack() },
            )
        }
        composable(Rutas.REVISION) {
            PantallaRevision(
                escaner = escaner,
                alAgregarPagina = { navController.navigate(Rutas.CAMARA) },
                alPdfCreado = {
                    navController.navigate(Rutas.INICIO) {
                        popUpTo(Rutas.INICIO) { inclusive = true }
                    }
                },
                alDescartar = {
                    escaner.descartarDocumento()
                    navController.popBackStack(Rutas.INICIO, inclusive = false)
                },
            )
        }
    }
}
