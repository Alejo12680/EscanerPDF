package com.fabio.escanerpdf.ui.filtros

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.datos.Filtro
import com.fabio.escanerpdf.ui.componentes.BotonDegradado
import com.fabio.escanerpdf.ui.componentes.BotonSuave
import com.fabio.escanerpdf.ui.componentes.ImagenConZoom
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.AzulSuaveBorde
import com.fabio.escanerpdf.ui.theme.PistaDeslizador
import com.fabio.escanerpdf.ui.theme.TextoSecundario
import com.fabio.escanerpdf.viewmodel.EscanerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFiltros(
    escaner: EscanerViewModel,
    alVolver: () -> Unit,
    alOtraPagina: () -> Unit,
    alTerminar: () -> Unit,
    alSiguienteFoto: () -> Unit,
) {
    val ocupado = escaner.ocupado
    val pagina = escaner.paginaFiltrada
    val importacion = escaner.importacion

    BackHandler { if (!ocupado) alVolver() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (importacion != null) "Foto ${importacion.actual} de ${importacion.total}" else "Elige un filtro")
                },
                navigationIcon = {
                    IconButton(onClick = alVolver, enabled = !ocupado) {
                        Icon(painterResource(R.drawable.ic_atras), contentDescription = "Volver a los bordes")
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
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PistaDeslizador),
                contentAlignment = Alignment.Center,
            ) {
                if (pagina != null) {
                    val imagen = remember(pagina) { pagina.asImageBitmap() }
                    ImagenConZoom(imagen, Modifier.fillMaxSize())
                }
                if (ocupado) CircularProgressIndicator()
            }

            Text(
                "Pellizca o toca dos veces para acercar",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )

            TiraFiltros(
                miniaturas = escaner.miniaturasFiltros,
                elegido = escaner.filtro,
                habilitado = !ocupado,
                alElegir = escaner::elegirFiltro,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val puedeAceptar = !ocupado && pagina != null
                if (importacion?.quedanMas == true) {
                    BotonDegradado(
                        onClick = { escaner.aceptarPagina(alTerminar = alTerminar, alSiguienteFoto = alSiguienteFoto) },
                        enabled = puedeAceptar,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Siguiente foto")
                        Spacer(Modifier.width(4.dp))
                        Icon(painterResource(R.drawable.ic_siguiente), contentDescription = null)
                    }
                    return@Row
                }
                BotonSuave(
                    onClick = { escaner.aceptarPagina(alTerminar = alOtraPagina, alSiguienteFoto = alSiguienteFoto) },
                    enabled = puedeAceptar,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(painterResource(R.drawable.ic_agregar), contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Otra página")
                }
                BotonDegradado(
                    onClick = { escaner.aceptarPagina(alTerminar = alTerminar, alSiguienteFoto = alSiguienteFoto) },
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
private fun TiraFiltros(
    miniaturas: Map<Filtro, Bitmap>,
    elegido: Filtro,
    habilitado: Boolean,
    alElegir: (Filtro) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Filtro.entries.forEach { filtro ->
            OpcionFiltro(
                filtro = filtro,
                miniatura = miniaturas[filtro],
                elegido = filtro == elegido,
                habilitado = habilitado,
                alElegir = { alElegir(filtro) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun OpcionFiltro(
    filtro: Filtro,
    miniatura: Bitmap?,
    elegido: Boolean,
    habilitado: Boolean,
    alElegir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val forma = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .selectable(selected = elegido, enabled = habilitado, role = Role.RadioButton, onClick = alElegir)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(forma)
                .background(PistaDeslizador)
                .border(
                    width = if (elegido) 2.5.dp else 1.dp,
                    color = if (elegido) AzulBotonOscuro else AzulSuaveBorde,
                    shape = forma,
                ),
        ) {
            if (miniatura != null) {
                val imagen = remember(miniatura) { miniatura.asImageBitmap() }
                Image(
                    bitmap = imagen,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            filtro.etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = if (elegido) AzulBotonOscuro else TextoSecundario,
            fontWeight = if (elegido) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}
