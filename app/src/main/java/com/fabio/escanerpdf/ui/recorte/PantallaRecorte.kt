package com.fabio.escanerpdf.ui.recorte

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.datos.Filtro
import com.fabio.escanerpdf.ui.componentes.BotonDegradado
import com.fabio.escanerpdf.ui.componentes.BotonSuave
import com.fabio.escanerpdf.ui.theme.TextoSecundario
import com.fabio.escanerpdf.viewmodel.EscanerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRecorte(
    escaner: EscanerViewModel,
    alRepetir: () -> Unit,
    alOtraPagina: () -> Unit,
    alTerminar: () -> Unit,
) {
    val ocupado = escaner.ocupado
    val imagen = escaner.vistaPrevia
    val importacion = escaner.importacion

    BackHandler { if (!ocupado) alRepetir() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (importacion != null) "Foto ${importacion.actual} de ${importacion.total}" else "Ajusta los bordes")
                },
                navigationIcon = {
                    IconButton(onClick = alRepetir, enabled = !ocupado) {
                        Icon(painterResource(R.drawable.ic_atras), contentDescription = "Volver a la cámara")
                    }
                },
                actions = {
                    val esImportada = importacion != null
                    BotonSuave(
                        onClick = { if (esImportada) escaner.omitirFoto(alTerminar = alOtraPagina) else alRepetir() },
                        enabled = !ocupado,
                        modifier = Modifier.padding(end = 12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        val icono = if (esImportada) R.drawable.ic_cerrar else R.drawable.ic_repetir
                        Icon(painterResource(icono), contentDescription = null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (esImportada) "Omitir" else "Repetir")
                    }
                },
            )
        },
    ) { relleno ->
        Column(Modifier.padding(relleno).fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    imagen != null -> EditorEsquinas(
                        imagen = imagen,
                        esquinas = escaner.esquinas,
                        alCambiarEsquinas = escaner::cambiarEsquinas,
                        habilitado = !ocupado,
                    )
                    !ocupado -> FotoNoDisponible(alRepetir)
                }
                if (ocupado) CircularProgressIndicator()
            }

            val puedeEditar = !ocupado && imagen != null
            val sinRecortar = escaner.sinRecortar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HerramientaRecorte(
                    icono = R.drawable.ic_rotar_izquierda,
                    texto = "Rotar a la izquierda",
                    habilitado = puedeEditar,
                    alTocar = { escaner.girar(horario = false) },
                    modifier = Modifier.weight(1f),
                )
                HerramientaRecorte(
                    icono = R.drawable.ic_rotar_derecha,
                    texto = "Rotar a la derecha",
                    habilitado = puedeEditar,
                    alTocar = { escaner.girar(horario = true) },
                    modifier = Modifier.weight(1f),
                )
                HerramientaRecorte(
                    icono = if (sinRecortar) R.drawable.ic_recortar else R.drawable.ic_sin_recortar,
                    texto = if (sinRecortar) "Recortar" else "Sin recortar",
                    habilitado = puedeEditar,
                    alTocar = escaner::alternarSinRecortar,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                Filtro.entries.forEach { opcion ->
                    FilterChip(
                        selected = opcion == escaner.filtro,
                        onClick = { escaner.elegirFiltro(opcion) },
                        label = { Text(opcion.etiqueta) },
                        enabled = !ocupado,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val puedeAceptar = !ocupado && imagen != null
                if (importacion?.quedanMas == true) {
                    BotonDegradado(
                        onClick = { escaner.aceptarPagina(alTerminar = alOtraPagina) },
                        enabled = puedeAceptar,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Siguiente")
                        Spacer(Modifier.width(4.dp))
                        Icon(painterResource(R.drawable.ic_siguiente), contentDescription = null)
                    }
                    return@Row
                }
                BotonSuave(
                    onClick = { escaner.aceptarPagina(alTerminar = alOtraPagina) },
                    enabled = puedeAceptar,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(painterResource(R.drawable.ic_agregar), contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Otra página")
                }
                BotonDegradado(
                    onClick = { escaner.aceptarPagina(alTerminar = alTerminar) },
                    enabled = puedeAceptar,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(painterResource(R.drawable.ic_check), contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Listo")
                }
            }
        }
    }
}

@Composable
private fun HerramientaRecorte(
    @DrawableRes icono: Int,
    texto: String,
    habilitado: Boolean,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .alpha(if (habilitado) 1f else 0.4f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = habilitado, role = Role.Button, onClick = alTocar)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(icono), contentDescription = null, modifier = Modifier.size(24.dp), tint = TextoSecundario)
        Spacer(Modifier.height(2.dp))
        Text(
            texto,
            style = MaterialTheme.typography.labelSmall,
            color = TextoSecundario,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun FotoNoDisponible(alRepetir: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "La foto ya no está disponible.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        BotonDegradado(onClick = alRepetir) { Text("Tomar otra foto") }
    }
}
