package com.fabio.escanerpdf.ui.inicio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.datos.CarpetaPdf
import com.fabio.escanerpdf.datos.DocumentoPdf
import com.fabio.escanerpdf.ui.componentes.BotonCristal
import com.fabio.escanerpdf.ui.componentes.DeslizarParaEscanear
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.GrisFondoClaro
import com.fabio.escanerpdf.ui.theme.GrisFondoOscuro
import com.fabio.escanerpdf.viewmodel.InicioViewModel
import kotlinx.coroutines.launch
import java.io.File

private val FondoInicio = Brush.verticalGradient(listOf(Color.White, GrisFondoClaro, GrisFondoOscuro))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    pdfResaltado: File?,
    alEscanear: (String?) -> Unit,
    alCerrarApp: () -> Unit,
    inicioViewModel: InicioViewModel = viewModel(),
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val estadoSnackbar = remember { SnackbarHostState() }
    val carpetaAbierta = inicioViewModel.carpetaAbierta

    var documentoPorBorrar by remember { mutableStateOf<DocumentoPdf?>(null) }
    var documentoPorGuardar by remember { mutableStateOf<DocumentoPdf?>(null) }
    var documentoPorMover by remember { mutableStateOf<DocumentoPdf?>(null) }
    var carpetaPorBorrar by remember { mutableStateOf<CarpetaPdf?>(null) }
    var carpetaPorColorear by remember { mutableStateOf<CarpetaPdf?>(null) }
    var pedidoNombre by remember { mutableStateOf<PedidoNombre?>(null) }

    LaunchedEffect(Unit) { inicioViewModel.entrar(pdfResaltado) }

    BackHandler(enabled = carpetaAbierta != null) { inicioViewModel.cerrarCarpeta() }

    val mensaje = inicioViewModel.mensaje
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            estadoSnackbar.showSnackbar(mensaje)
            inicioViewModel.mensajeMostrado()
        }
    }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        val documento = documentoPorGuardar
        documentoPorGuardar = null
        if (concedido && documento != null) {
            inicioViewModel.guardarEnDescargas(documento)
        } else if (!concedido) {
            inicioViewModel.mostrarMensaje("Sin el permiso de almacenamiento no se puede guardar en Descargas")
        }
    }

    fun guardarEnDescargas(documento: DocumentoPdf) {
        val necesitaPermiso = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        if (necesitaPermiso) {
            documentoPorGuardar = documento
            lanzadorPermiso.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            inicioViewModel.guardarEnDescargas(documento)
        }
    }

    fun opcionesDe(documento: DocumentoPdf): List<OpcionMenu> = listOf(
        OpcionMenu(R.drawable.ic_compartir, "Compartir") {
            compartirPdf(contexto, inicioViewModel.uriCompartible(documento), documento.nombre)
        },
        OpcionMenu(R.drawable.ic_descargar, "Descargar") { guardarEnDescargas(documento) },
        OpcionMenu(R.drawable.ic_mover, "Mover a carpeta") { documentoPorMover = documento },
        OpcionMenu(R.drawable.ic_borrar_contorno, "Borrar", peligrosa = true) { documentoPorBorrar = documento },
    )

    fun opcionesDe(carpeta: CarpetaPdf): List<OpcionMenu> = listOf(
        OpcionMenu(R.drawable.ic_renombrar, "Renombrar") { pedidoNombre = PedidoNombre.Renombrar(carpeta) },
        OpcionMenu(R.drawable.ic_paleta, "Cambiar color") { carpetaPorColorear = carpeta },
        OpcionMenu(R.drawable.ic_compartir, "Compartir") {
            alcance.launch {
                val uris = inicioViewModel.urisDeCarpeta(carpeta)
                if (uris.isEmpty()) {
                    inicioViewModel.mostrarMensaje("La carpeta \"${carpeta.nombre}\" está vacía")
                } else {
                    compartirPdfs(contexto, uris, carpeta.nombre)
                }
            }
        },
        OpcionMenu(R.drawable.ic_borrar_contorno, "Borrar", peligrosa = true) { carpetaPorBorrar = carpeta },
    )

    Scaffold(
        modifier = Modifier.background(FondoInicio),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    if (carpetaAbierta != null) {
                        IconButton(onClick = inicioViewModel::cerrarCarpeta) {
                            Icon(painterResource(R.drawable.ic_atras), contentDescription = "Volver a Inicio")
                        }
                    }
                },
                title = {
                    if (carpetaAbierta != null) {
                        Text(
                            carpetaAbierta,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() },
                        )
                    } else {
                        Image(
                            painterResource(R.drawable.logo_nombre),
                            contentDescription = "EscanerPDF",
                            modifier = Modifier
                                .height(20.dp)
                                .semantics { heading() },
                        )
                    }
                },
                actions = {
                    BotonCristal(onClick = alCerrarApp, modifier = Modifier.padding(end = 12.dp)) {
                        Icon(painterResource(R.drawable.ic_cerrar), contentDescription = null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cerrar")
                    }
                },
            )
        },
        bottomBar = {
            DeslizarParaEscanear(
                alCompletar = { alEscanear(carpetaAbierta) },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            )
        },
        snackbarHost = { SnackbarHost(estadoSnackbar) },
    ) { relleno ->
        val documentos = inicioViewModel.documentos
        val carpetas = if (carpetaAbierta == null) inicioViewModel.carpetas else emptyList()
        val anchoPortada = with(LocalDensity.current) { ANCHO_PORTADA.roundToPx() }
        val altoPortada = with(LocalDensity.current) { ALTO_PORTADA.roundToPx() }
        when {
            documentos == null -> Unit
            documentos.isEmpty() && carpetaAbierta != null -> CarpetaVacia(Modifier.padding(relleno))
            documentos.isEmpty() && carpetas.isEmpty() -> SinDocumentos(Modifier.padding(relleno))
            else -> LazyColumn(
                modifier = Modifier
                    .padding(relleno)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (carpetaAbierta == null) {
                    item(key = "añadir carpeta") {
                        FilaAnadirCarpeta(alTocar = { pedidoNombre = PedidoNombre.Nueva(null) })
                    }
                    items(carpetas, key = { "carpeta/${it.nombre}" }) { carpeta ->
                        TarjetaCarpeta(
                            carpeta = carpeta,
                            alAbrir = { inicioViewModel.abrirCarpeta(carpeta.nombre) },
                            opciones = opcionesDe(carpeta),
                        )
                    }
                }
                items(documentos, key = { it.archivo.path }) { documento ->
                    val portada by produceState(
                        initialValue = inicioViewModel.portadaGuardada(documento),
                        documento, anchoPortada, altoPortada,
                    ) {
                        value = inicioViewModel.portada(documento, anchoPortada, altoPortada)
                    }
                    TarjetaDocumento(
                        documento = documento,
                        portada = portada,
                        resaltado = documento.archivo == pdfResaltado,
                        alAbrir = {
                            val uri = inicioViewModel.uriCompartible(documento)
                            if (!abrirPdf(contexto, uri)) {
                                inicioViewModel.mostrarMensaje("No hay ninguna app para ver PDF instalada")
                            }
                        },
                        opciones = opcionesDe(documento),
                    )
                }
            }
        }
    }

    documentoPorBorrar?.let { documento ->
        AlertDialog(
            onDismissRequest = { documentoPorBorrar = null },
            title = { Text("¿Borrar documento?") },
            text = {
                Text("\"${documento.nombre}\" se borrará de la app. Las copias que hayas guardado en Descargas no se borran.")
            },
            confirmButton = {
                TextButton(onClick = {
                    inicioViewModel.borrar(documento)
                    documentoPorBorrar = null
                }) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { documentoPorBorrar = null }) { Text("Cancelar") }
            },
        )
    }

    documentoPorMover?.let { documento ->
        PanelMoverACarpeta(
            documento = documento,
            carpetas = inicioViewModel.carpetas,
            carpetaActual = carpetaAbierta,
            alElegir = { carpeta ->
                inicioViewModel.mover(documento, carpeta)
                documentoPorMover = null
            },
            alNuevaCarpeta = {
                documentoPorMover = null
                pedidoNombre = PedidoNombre.Nueva(documento)
            },
            alCerrar = { documentoPorMover = null },
        )
    }

    pedidoNombre?.let { pedido ->
        DialogoNombreCarpeta(
            pedido = pedido,
            alConfirmar = { nombre ->
                when (pedido) {
                    is PedidoNombre.Nueva -> inicioViewModel.crearCarpeta(nombre, pedido.documentoParaMover)
                    is PedidoNombre.Renombrar -> inicioViewModel.renombrarCarpeta(pedido.carpeta, nombre)
                }
                pedidoNombre = null
            },
            alCancelar = { pedidoNombre = null },
        )
    }

    carpetaPorColorear?.let { carpeta ->
        PanelColorCarpeta(
            carpeta = carpeta,
            alElegir = { color ->
                inicioViewModel.cambiarColor(carpeta, color)
                carpetaPorColorear = null
            },
            alCerrar = { carpetaPorColorear = null },
        )
    }

    carpetaPorBorrar?.let { carpeta ->
        DialogoBorrarCarpeta(
            carpeta = carpeta,
            alConfirmar = {
                inicioViewModel.borrarCarpeta(carpeta)
                carpetaPorBorrar = null
            },
            alCancelar = { carpetaPorBorrar = null },
        )
    }
}

@Composable
private fun SinDocumentos(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(R.drawable.ilustracion_escanear),
            contentDescription = null,
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
        Text(
            "Escanea tus hojas en segundos",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Toma una foto, ajusta los bordes y guárdala como PDF. " +
                "Tus documentos se quedan en tu celular, sin internet.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Desliza el botón de abajo para empezar",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun CarpetaVacia(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(R.drawable.ic_carpeta),
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = AzulBotonOscuro.copy(alpha = 0.35f),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Esta carpeta está vacía",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Desliza el botón de abajo para escanear aquí, o usa «Mover a carpeta» en el menú de un PDF.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
