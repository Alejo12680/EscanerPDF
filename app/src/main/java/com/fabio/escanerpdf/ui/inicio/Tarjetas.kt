package com.fabio.escanerpdf.ui.inicio

import android.text.format.Formatter
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.datos.CarpetaPdf
import com.fabio.escanerpdf.datos.ColorCarpeta
import com.fabio.escanerpdf.datos.DocumentoPdf
import com.fabio.escanerpdf.datos.PortadaPdf
import com.fabio.escanerpdf.ui.componentes.DegradadoTarjeta
import com.fabio.escanerpdf.ui.theme.AzulBotonMedio
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.AzulMarino
import com.fabio.escanerpdf.ui.theme.TextoPrincipal
import java.text.DateFormat
import java.util.Date

internal val ANCHO_PORTADA = 56.dp
internal val ALTO_PORTADA = 74.dp
private const val DURACION_FUNDIDO = 150
private const val OPACIDAD_TARJETA = 0.7f
private const val OPACIDAD_CARPETA = 0.85f
private val FondoTarjeta = Brush.linearGradient(listOf(AzulMarino, AzulBotonOscuro).map { it.copy(alpha = OPACIDAD_TARJETA) })
private val SombraCercana = Shadow(radius = 6.dp, offset = DpOffset(0.dp, 3.dp), alpha = 0.3f)
private val BrilloExterior = Shadow(radius = 16.dp, offset = DpOffset((-6).dp, (-6).dp), color = Color.White, alpha = 1f)
private val BrilloInterior = Shadow(radius = 6.dp, offset = DpOffset(2.dp, 2.dp), color = Color.White, alpha = 0.6f)
private val Reflejo = Brush.verticalGradient(0f to Color.White.copy(alpha = 0.16f), 0.55f to Color.Transparent)
private val BordeBrillante = Brush.linearGradient(
    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.35f)),
)

internal class OpcionMenu(
    val icono: Int,
    val texto: String,
    val peligrosa: Boolean = false,
    val alTocar: () -> Unit,
)

internal val ColorCarpeta.tonos: List<Color>
    get() = when (this) {
        ColorCarpeta.AZUL -> listOf(AzulBotonOscuro, AzulBotonMedio)
        ColorCarpeta.TURQUESA -> listOf(Color(0xFF0A5A72), Color(0xFF1580A0))
        ColorCarpeta.VERDE -> listOf(Color(0xFF0A6248), Color(0xFF178A64))
        ColorCarpeta.MORADO -> listOf(Color(0xFF5B2BC4), Color(0xFF8458E8))
        ColorCarpeta.NARANJA -> listOf(Color(0xFF9C4208), Color(0xFFC86418))
        ColorCarpeta.ROJO -> listOf(Color(0xFFB4234A), Color(0xFFE04A6E))
        ColorCarpeta.GRIS -> listOf(Color(0xFF374151), Color(0xFF5B6576))
    }

private fun Modifier.estiloTarjeta(
    forma: Shape,
    fondo: Brush = FondoTarjeta,
    colorSombra: Color = AzulMarino,
): Modifier = this
    .dropShadow(forma, BrilloExterior)
    .dropShadow(forma, Shadow(radius = 22.dp, offset = DpOffset(4.dp, 12.dp), color = colorSombra, alpha = 0.6f))
    .dropShadow(forma, SombraCercana)
    .clip(forma)
    .background(fondo)
    .background(Reflejo)
    .innerShadow(forma, Shadow(radius = 14.dp, offset = DpOffset((-2).dp, (-3).dp), color = colorSombra, alpha = 0.25f))
    .innerShadow(forma, BrilloInterior)
    .border(1.dp, BordeBrillante, forma)

@Composable
internal fun TarjetaDocumento(
    documento: DocumentoPdf,
    portada: PortadaPdf?,
    resaltado: Boolean,
    alAbrir: () -> Unit,
    opciones: List<OpcionMenu>,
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
            .estiloTarjeta(forma)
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
        MenuTarjeta("Opciones del documento", opciones)
    }
}

@Composable
internal fun TarjetaCarpeta(carpeta: CarpetaPdf, alAbrir: () -> Unit, opciones: List<OpcionMenu>) {
    val fecha = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(carpeta.fechaModificacion))
    val forma = RoundedCornerShape(20.dp)
    val tonos = carpeta.color.tonos
    val fondo = remember(carpeta.color) { Brush.linearGradient(tonos.map { it.copy(alpha = OPACIDAD_CARPETA) }) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .estiloTarjeta(forma, fondo, colorSombra = tonos.first())
            .clickable(onClickLabel = "Abrir carpeta", role = Role.Button, onClick = alAbrir)
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(ANCHO_PORTADA)
                .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_carpeta),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = Color.White,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                carpeta.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${textoCantidad(carpeta.cantidadPdfs)} · $fecha",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
            )
        }
        MenuTarjeta("Opciones de la carpeta", opciones)
    }
}

@Composable
internal fun FilaAnadirCarpeta(alTocar: () -> Unit) {
    val formaIcono = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = alTocar)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(4.dp, formaIcono, spotColor = AzulBotonOscuro)
                .background(DegradadoTarjeta, formaIcono),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_carpeta_nueva),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = Color.White,
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            "Añadir carpeta",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal,
        )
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
private fun MenuTarjeta(descripcion: String, opciones: List<OpcionMenu>) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { abierto = true }) {
            Image(
                painterResource(R.drawable.ic_menu_opciones),
                contentDescription = descripcion,
                modifier = Modifier.size(36.dp),
            )
        }
        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White,
        ) {
            for (opcion in opciones) {
                val color = if (opcion.peligrosa) MaterialTheme.colorScheme.error else TextoPrincipal
                DropdownMenuItem(
                    text = { Text(opcion.texto, color = color) },
                    leadingIcon = { Icon(painterResource(opcion.icono), contentDescription = null, tint = color) },
                    onClick = {
                        abierto = false
                        opcion.alTocar()
                    },
                )
            }
        }
    }
}

internal fun textoCantidad(cantidad: Int): String = when (cantidad) {
    0 -> "Vacía"
    1 -> "1 PDF"
    else -> "$cantidad PDF"
}

private fun textoPaginas(paginas: Int): String = if (paginas == 1) "1 página" else "$paginas páginas"
