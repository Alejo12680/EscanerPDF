package com.fabio.escanerpdf.ui.inicio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.datos.DocumentoPdf
import com.fabio.escanerpdf.datos.PortadaPdf
import com.fabio.escanerpdf.ui.componentes.BotonCristal
import com.fabio.escanerpdf.ui.componentes.DeslizarParaEscanear
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.AzulMarino
import com.fabio.escanerpdf.ui.theme.GrisFondoClaro
import com.fabio.escanerpdf.ui.theme.GrisFondoOscuro
import com.fabio.escanerpdf.ui.theme.TextoPrincipal
import com.fabio.escanerpdf.viewmodel.InicioViewModel
import java.io.File
import java.text.DateFormat
import java.util.Date

private val ANCHO_PORTADA = 56.dp
private const val DURACION_FUNDIDO = 150
private val ALTO_PORTADA = 74.dp
private val FondoInicio = Brush.verticalGradient(listOf(Color.White, GrisFondoClaro, GrisFondoOscuro))
private const val OPACIDAD_TARJETA = 0.7f
private val FondoTarjeta = Brush.linearGradient(listOf(AzulMarino, AzulBotonOscuro).map { it.copy(alpha = OPACIDAD_TARJETA) })
private val SombraLejana = Shadow(radius = 22.dp, offset = DpOffset(4.dp, 12.dp), color = AzulMarino, alpha = 0.6f)
private val SombraCercana = Shadow(radius = 6.dp, offset = DpOffset(0.dp, 3.dp), alpha = 0.3f)
private val BrilloExterior = Shadow(radius = 16.dp, offset = DpOffset((-6).dp, (-6).dp), color = Color.White, alpha = 1f)
private val BrilloInterior = Shadow(radius = 6.dp, offset = DpOffset(2.dp, 2.dp), color = Color.White, alpha = 0.6f)
private val SombraInterior = Shadow(radius = 14.dp, offset = DpOffset((-2).dp, (-3).dp), color = AzulMarino, alpha = 0.25f)
private val Reflejo = Brush.verticalGradient(0f to Color.White.copy(alpha = 0.16f), 0.55f to Color.Transparent)
private val BordeBrillante = Brush.linearGradient(
    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.35f)),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    pdfResaltado: File?,
    alEscanear: () -> Unit,
    alCerrarApp: () -> Unit,
    inicioViewModel: InicioViewModel = viewModel(),
) {
    val contexto = LocalContext.current
    val estadoSnackbar = remember { SnackbarHostState() }

    var documentoPorBorrar by remember { mutableStateOf<DocumentoPdf?>(null) }
    var documentoPorGuardar by remember { mutableStateOf<DocumentoPdf?>(null) }

    LaunchedEffect(Unit) { inicioViewModel.refrescar() }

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

    Scaffold(
        modifier = Modifier.background(FondoInicio),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Image(
                        painterResource(R.drawable.logo_nombre),
                        contentDescription = "EscanerPDF",
                        modifier = Modifier
                            .height(20.dp)
                            .semantics { heading() },
                    )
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
                alCompletar = alEscanear,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            )
        },
        snackbarHost = { SnackbarHost(estadoSnackbar) },
    ) { relleno ->
        val documentos = inicioViewModel.documentos
        val anchoPortada = with(LocalDensity.current) { ANCHO_PORTADA.roundToPx() }
        val altoPortada = with(LocalDensity.current) { ALTO_PORTADA.roundToPx() }
        when {
            documentos == null -> Unit
            documentos.isEmpty() -> SinDocumentos(Modifier.padding(relleno))
            else -> LazyColumn(
                modifier = Modifier
                    .padding(relleno)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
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
                        alCompartir = {
                            compartirPdf(contexto, inicioViewModel.uriCompartible(documento), documento.nombre)
                        },
                        alGuardar = { guardarEnDescargas(documento) },
                        alBorrar = { documentoPorBorrar = documento },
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
private fun TarjetaDocumento(
    documento: DocumentoPdf,
    portada: PortadaPdf?,
    resaltado: Boolean,
    alAbrir: () -> Unit,
    alCompartir: () -> Unit,
    alGuardar: () -> Unit,
    alBorrar: () -> Unit,
) {
    val contexto = LocalContext.current
    val fecha = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(documento.fechaModificacion))
    val tamano = Formatter.formatShortFileSize(contexto, documento.tamanoBytes)
    val detalle = portada?.let { "${textoPaginas(it.paginas)} · $tamano" } ?: tamano
    val forma = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(forma, BrilloExterior)
            .dropShadow(forma, SombraLejana)
            .dropShadow(forma, SombraCercana)
            .clip(forma)
            .background(FondoTarjeta)
            .background(Reflejo)
            .innerShadow(forma, SombraInterior)
            .innerShadow(forma, BrilloInterior)
            .border(1.dp, BordeBrillante, forma)
            .clickable(onClickLabel = "Abrir", role = Role.Button, onClick = alAbrir)
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Portada(portada)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                documento.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            if (resaltado) {
                Text(
                    "Recién creado",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .background(Color.White.copy(alpha = 0.22f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            } else {
                Text(fecha, style = MaterialTheme.typography.bodySmall, color = Color.White)
            }
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
        MenuDocumento(alCompartir = alCompartir, alGuardar = alGuardar, alBorrar = alBorrar)
    }
}

@Composable
private fun Portada(portada: PortadaPdf?) {
    val forma = RoundedCornerShape(8.dp)
    Crossfade(
        targetState = portada,
        animationSpec = tween(DURACION_FUNDIDO),
        label = "portada",
        modifier = Modifier
            .size(ANCHO_PORTADA, ALTO_PORTADA)
            .shadow(3.dp, forma)
            .background(Color.White),
    ) { actual ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (actual != null) {
                val imagen = remember(actual) { actual.imagen.asImageBitmap() }
                val horizontal = imagen.width > imagen.height
                Image(
                    bitmap = imagen,
                    contentDescription = null,
                    contentScale = if (horizontal) ContentScale.Fit else ContentScale.Crop,
                    alignment = if (horizontal) Alignment.Center else Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    painterResource(R.drawable.ic_pdf),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = AzulBotonOscuro,
                )
            }
        }
    }
}

@Composable
private fun MenuDocumento(alCompartir: () -> Unit, alGuardar: () -> Unit, alBorrar: () -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { abierto = true }) {
            Image(
                painterResource(R.drawable.ic_menu_opciones),
                contentDescription = "Opciones del documento",
                modifier = Modifier.size(36.dp),
            )
        }
        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White,
        ) {
            OpcionMenu(R.drawable.ic_compartir, "Compartir", TextoPrincipal) {
                abierto = false
                alCompartir()
            }
            OpcionMenu(R.drawable.ic_descargar, "Descargar", TextoPrincipal) {
                abierto = false
                alGuardar()
            }
            OpcionMenu(R.drawable.ic_borrar_contorno, "Borrar", MaterialTheme.colorScheme.error) {
                abierto = false
                alBorrar()
            }
        }
    }
}

@Composable
private fun OpcionMenu(@DrawableRes icono: Int, texto: String, color: Color, alTocar: () -> Unit) {
    DropdownMenuItem(
        text = { Text(texto, color = color) },
        leadingIcon = { Icon(painterResource(icono), contentDescription = null, tint = color) },
        onClick = alTocar,
    )
}

private fun textoPaginas(paginas: Int): String = if (paginas == 1) "1 página" else "$paginas páginas"
