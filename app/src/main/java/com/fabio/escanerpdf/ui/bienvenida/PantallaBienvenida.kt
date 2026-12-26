package com.fabio.escanerpdf.ui.bienvenida

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.ui.componentes.DegradadoAzulado
import com.fabio.escanerpdf.ui.componentes.LINEA_EN_REPOSO
import com.fabio.escanerpdf.ui.componentes.LogoAnimado
import com.fabio.escanerpdf.ui.componentes.ResplandorLogo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DURACION_VELO = 600

@Composable
fun PantallaBienvenida(alTerminar: () -> Unit) {
    val alTerminarActual by rememberUpdatedState(alTerminar)
    val colorArranque = colorResource(R.color.fondo_bienvenida)
    val contexto = LocalContext.current
    val sonido = remember { SonidoBienvenida(contexto) }
    DisposableEffect(sonido) { onDispose { sonido.liberar() } }
    val aparicion = remember { Animatable(0f) }
    val nombre = remember { Animatable(0f) }
    val linea = remember { Animatable(0f) }
    val mas = remember { Animatable(0f) }
    val velo = remember { Animatable(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 1f else 0f) }

    LaunchedEffect(Unit) {
        launch { velo.animateTo(0f, tween(DURACION_VELO, easing = FastOutSlowInEasing)) }
        launch { aparicion.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
        launch {
            delay(350)
            nombre.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        }
        delay(250)
        linea.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        linea.animateTo(LINEA_EN_REPOSO, tween(350, easing = FastOutSlowInEasing))
        sonido.reproducirMas()
        mas.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        delay(300)
        alTerminarActual()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DegradadoAzulado),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(360.dp)
                .background(ResplandorLogo),
        )
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = velo.value }
                .background(colorArranque),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = aparicion.value
                scaleX = 0.85f + 0.15f * aparicion.value
                scaleY = 0.85f + 0.15f * aparicion.value
            },
        ) {
            LogoAnimado(
                modifier = Modifier.width(120.dp),
                posicionLinea = { linea.value },
                escalaMas = { mas.value },
            )
            Spacer(Modifier.height(28.dp))
            Image(
                painterResource(R.drawable.logo_nombre),
                contentDescription = "EscanerPDF",
                modifier = Modifier
                    .width(240.dp)
                    .graphicsLayer {
                        alpha = nombre.value
                        translationY = (1f - nombre.value) * 16.dp.toPx()
                    },
            )
        }
    }
}
