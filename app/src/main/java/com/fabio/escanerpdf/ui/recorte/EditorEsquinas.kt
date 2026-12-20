package com.fabio.escanerpdf.ui.recorte

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.magnifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.datos.Punto
import com.fabio.escanerpdf.procesamiento.GeometriaRecorte
import com.fabio.escanerpdf.ui.theme.Naranja

private val LADO_MINIMO_PUNTO_MEDIO = 56.dp

@Composable
fun EditorEsquinas(
    imagen: Bitmap,
    esquinas: List<Punto>,
    alCambiarEsquinas: (List<Punto>) -> Unit,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
) {
    val imagenCompose = remember(imagen) { imagen.asImageBitmap() }

    val esquinasActuales by rememberUpdatedState(esquinas)
    val cambiarEsquinas by rememberUpdatedState(alCambiarEsquinas)
    val habilitadoActual by rememberUpdatedState(habilitado)

    var puntoArrastrado by remember { mutableIntStateOf(-1) }
    var posicionDedo by remember { mutableStateOf(Offset.Unspecified) }

    Box(modifier.aspectRatio(imagen.width.toFloat() / imagen.height)) {
        Image(
            bitmap = imagenCompose,
            contentDescription = "Foto a recortar",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        Canvas(
            Modifier
                .fillMaxSize()
                .magnifier(
                    sourceCenter = { posicionDedo },
                    magnifierCenter = {
                        val separacion = 90.dp.toPx()
                        if (posicionDedo.y > separacion * 1.5f) posicionDedo - Offset(0f, separacion)
                        else posicionDedo + Offset(0f, separacion)
                    },
                    zoom = 2.5f,
                    size = DpSize(110.dp, 110.dp),
                    cornerRadius = 55.dp,
                )
                .pointerInput(Unit) {
                    val radioToque = 48.dp.toPx()
                    val ladoMinimo = LADO_MINIMO_PUNTO_MEDIO.toPx()
                    awaitEachGesture {
                        val toque = awaitFirstDown()
                        if (!habilitadoActual) return@awaitEachGesture
                        val ancho = size.width.toFloat()
                        val alto = size.height.toFloat()
                        val inicio = esquinasActuales
                        val puntos = puntosEditables(inicio, ancho, alto, ladoMinimo)
                        val indice = puntoMasCercano(toque.position, puntos, radioToque)
                        if (indice < 0) return@awaitEachGesture

                        toque.consume()
                        val desfase = posicion(indice, inicio, ancho, alto) - toque.position
                        puntoArrastrado = indice
                        posicionDedo = toque.position + desfase
                        try {
                            drag(toque.id) { cambio ->
                                cambio.consume()
                                val nuevas = if (indice < 4) {
                                    val destino = cambio.position + desfase
                                    val punto = Punto((destino.x / ancho).coerceIn(0f, 1f), (destino.y / alto).coerceIn(0f, 1f))
                                    inicio.toMutableList().also { it[indice] = punto }
                                } else {
                                    val avance = cambio.position - toque.position
                                    GeometriaRecorte.moverLado(inicio, indice - 4, avance.x, avance.y, ancho, alto)
                                }
                                cambiarEsquinas(nuevas)
                                posicionDedo = posicion(indice, nuevas, ancho, alto)
                            }
                        } finally {
                            puntoArrastrado = -1
                            posicionDedo = Offset.Unspecified
                        }
                    }
                },
        ) {
            val vertices = esquinas.map { Offset(it.x * size.width, it.y * size.height) }
            val contorno = Path().apply {
                moveTo(vertices[0].x, vertices[0].y)
                for (vertice in vertices.drop(1)) lineTo(vertice.x, vertice.y)
                close()
            }
            drawPath(contorno, color = Naranja.copy(alpha = 0.18f))
            drawPath(contorno, color = Naranja, style = Stroke(width = 2.dp.toPx()))

            puntosEditables(esquinas, size.width, size.height, LADO_MINIMO_PUNTO_MEDIO.toPx())
                .forEachIndexed { indice, punto ->
                    if (punto == null) return@forEachIndexed
                    val radio = if (indice == puntoArrastrado) 11.dp.toPx() else 8.dp.toPx()
                    drawCircle(Color.White, radius = radio, center = punto)
                    drawCircle(Naranja, radius = radio, center = punto, style = Stroke(width = 2.5.dp.toPx()))
                }
        }
    }
}

private fun posicion(indice: Int, esquinas: List<Punto>, ancho: Float, alto: Float): Offset {
    val punto = if (indice < 4) esquinas[indice] else GeometriaRecorte.puntoMedio(esquinas, indice - 4)
    return Offset(punto.x * ancho, punto.y * alto)
}

private fun puntosEditables(esquinas: List<Punto>, ancho: Float, alto: Float, ladoMinimo: Float): List<Offset?> =
    List(8) { indice ->
        val punto = posicion(indice, esquinas, ancho, alto)
        if (indice < 4) return@List punto
        val lado = indice - 4
        val largo = (posicion((lado + 1) % 4, esquinas, ancho, alto) - posicion(lado, esquinas, ancho, alto)).getDistance()
        punto.takeIf { largo >= ladoMinimo }
    }

private fun puntoMasCercano(toque: Offset, puntos: List<Offset?>, radio: Float): Int {
    val distancias = puntos.map { punto -> punto?.let { (it - toque).getDistance() } ?: Float.POSITIVE_INFINITY }
    val masCercano = distancias.indices.minBy { distancias[it] }
    return if (distancias[masCercano] <= radio) masCercano else -1
}
