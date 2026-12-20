package com.fabio.escanerpdf.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize

private const val ESCALA_MAXIMA = 6f
private const val ESCALA_DOBLE_TOQUE = 3f

@Composable
fun ImagenConZoom(imagen: ImageBitmap, modifier: Modifier = Modifier) {
    var escala by remember { mutableFloatStateOf(1f) }
    var desplazamiento by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .clipToBounds()
            .pointerInput(Unit) {
                detectTransformGestures { centro, paneo, zoom, _ ->
                    val escalaAnterior = escala
                    val escalaNueva = (escala * zoom).coerceIn(1f, ESCALA_MAXIMA)
                    val nuevo = (desplazamiento + centro / escalaAnterior) - (centro / escalaNueva + paneo / escalaAnterior)
                    desplazamiento = limitar(nuevo, escalaNueva, size)
                    escala = escalaNueva
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { punto ->
                    if (escala > 1f) {
                        escala = 1f
                        desplazamiento = Offset.Zero
                    } else {
                        desplazamiento = limitar(punto - punto / ESCALA_DOBLE_TOQUE, ESCALA_DOBLE_TOQUE, size)
                        escala = ESCALA_DOBLE_TOQUE
                    }
                })
            },
    ) {
        Image(
            bitmap = imagen,
            contentDescription = "Página ampliada",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = escala
                    scaleY = escala
                    translationX = -desplazamiento.x * escala
                    translationY = -desplazamiento.y * escala
                },
        )
    }
}

private fun limitar(desplazamiento: Offset, escala: Float, tamano: IntSize): Offset {
    val maximoX = tamano.width * (1f - 1f / escala)
    val maximoY = tamano.height * (1f - 1f / escala)
    return Offset(desplazamiento.x.coerceIn(0f, maximoX), desplazamiento.y.coerceIn(0f, maximoY))
}
