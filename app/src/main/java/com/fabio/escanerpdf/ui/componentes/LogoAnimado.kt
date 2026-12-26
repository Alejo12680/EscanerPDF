package com.fabio.escanerpdf.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.ui.theme.AzulBotonClaro
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro

val DegradadoAzulado = Brush.verticalGradient(listOf(AzulBotonClaro, AzulBotonOscuro))
val ResplandorLogo = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.75f), Color.Transparent))

private const val ANCHO_LOGO = 292f
private const val ALTO_LOGO = 326f
private const val CENTRO_LINEA = 109.3f / ALTO_LOGO
private const val LINEA_ARRIBA = 34f / ALTO_LOGO
private const val LINEA_ABAJO = 176f / ALTO_LOGO
private val ORIGEN_MAS = TransformOrigin(246.6f / ANCHO_LOGO, 21.8f / ALTO_LOGO)

const val LINEA_EN_REPOSO = (CENTRO_LINEA - LINEA_ARRIBA) / (LINEA_ABAJO - LINEA_ARRIBA)

@Composable
fun LogoAnimado(
    modifier: Modifier = Modifier,
    posicionLinea: () -> Float = { LINEA_EN_REPOSO },
    escalaMas: () -> Float = { 1f },
) {
    Box(modifier.aspectRatio(ANCHO_LOGO / ALTO_LOGO)) {
        Image(painterResource(R.drawable.logo_base), contentDescription = null, modifier = Modifier.fillMaxSize())
        Image(
            painterResource(R.drawable.logo_linea),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val centro = LINEA_ARRIBA + posicionLinea() * (LINEA_ABAJO - LINEA_ARRIBA)
                    translationY = (centro - CENTRO_LINEA) * size.height
                },
        )
        Image(
            painterResource(R.drawable.logo_mas),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = escalaMas()
                    scaleY = escalaMas()
                    transformOrigin = ORIGEN_MAS
                },
        )
    }
}
