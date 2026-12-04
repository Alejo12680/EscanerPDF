package com.fabio.escanerpdf.ui.inicio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.shadow.Shadow as SombraDifusa
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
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
import com.fabio.escanerpdf.ui.componentes.BotonCristal
import com.fabio.escanerpdf.ui.componentes.DeslizarParaEscanear
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.AzulTarjetaMedio
import com.fabio.escanerpdf.ui.theme.TextoSecundario
import com.fabio.escanerpdf.viewmodel.InicioViewModel
import java.io.File
import java.text.DateFormat
import java.util.Date

private val DESVANECIDO_TARJETA = 32.dp
private val SombraLejana = SombraDifusa(radius = 20.dp, offset = DpOffset(0.dp, 10.dp), alpha = 0.26f)
private val SombraCercana = SombraDifusa(radius = 4.dp, offset = DpOffset(0.dp, 2.dp), alpha = 0.14f)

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
        topBar = {
            TopAppBar(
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
        when {
            documentos == null -> Unit
            documentos.isEmpty() -> SinDocumentos(Modifier.padding(relleno))
            else -> LazyColumn(
                modifier = Modifier.padding(relleno),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(documentos, key = { it.archivo.path }) { documento ->
                    TarjetaDocumento(
                        documento = documento,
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
    val forma = RoundedCornerShape(20.dp)
    val sombraTexto = Shadow(Color.Black.copy(alpha = 0.3f), Offset(0f, 2f), 4f)
    val linea = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(forma, SombraLejana)
            .dropShadow(forma, SombraCercana)
            .clip(forma)
            .background(Color.White),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val inicioDesvanecido = (1f - DESVANECIDO_TARJETA.toPx() / size.height).coerceIn(0f, 1f)
                    val degradado = Brush.verticalGradient(
                        0f to AzulBotonOscuro,
                        inicioDesvanecido to AzulTarjetaMedio,
                        1f to Color.White,
                    )
                    onDrawBehind { drawRect(degradado) }
                }
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = DESVANECIDO_TARJETA),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(R.drawable.ic_pdf),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Color.White,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    documento.nombre,
                    style = MaterialTheme.typography.titleMedium.copy(shadow = sombraTexto),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (resaltado) "Recién creado · $tamano" else "$fecha · $tamano",
                    style = MaterialTheme.typography.bodySmall.copy(shadow = sombraTexto),
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
        }
        HorizontalDivider(color = linea)
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            BotonAccion(R.drawable.ic_abrir, "Abrir", "Abrir", alAbrir, Modifier.weight(1f))
            VerticalDivider(color = linea)
            BotonAccion(R.drawable.ic_compartir, "Compartir", "Compartir", alCompartir, Modifier.weight(1f))
            VerticalDivider(color = linea)
            BotonAccion(R.drawable.ic_descargar, "Descargas", "Guardar en Descargas", alGuardar, Modifier.weight(1f))
            VerticalDivider(color = linea)
            BotonAccion(R.drawable.ic_borrar_contorno, "Borrar", "Borrar", alBorrar, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BotonAccion(
    @DrawableRes icono: Int,
    texto: String,
    descripcion: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(onClick = alTocar)
            .semantics { contentDescription = descripcion }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(icono), contentDescription = null, modifier = Modifier.size(22.dp), tint = TextoSecundario)
        Spacer(Modifier.height(4.dp))
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            color = TextoSecundario,
            maxLines = 1,
        )
    }
}
