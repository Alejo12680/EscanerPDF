package com.fabio.escanerpdf.ui.revision

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.ui.componentes.DegradadoAzulado
import com.fabio.escanerpdf.ui.componentes.LINEA_EN_REPOSO
import com.fabio.escanerpdf.ui.componentes.LogoAnimado
import com.fabio.escanerpdf.ui.componentes.ResplandorLogo
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.TextoPrincipal

@Composable
fun CapaCreandoPdf(listo: Boolean, totalPaginas: Int) {
    val escaneo = rememberInfiniteTransition(label = "escaneo")
    val linea = escaneo.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "linea",
    )
    val colorTextoSuave = TextoPrincipal.copy(alpha = 0.7f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DegradadoAzulado)
            .background(ResplandorLogo)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LogoAnimado(
            modifier = Modifier.width(110.dp),
            posicionLinea = { if (listo) LINEA_EN_REPOSO else linea.value },
        )
        Spacer(Modifier.height(32.dp))
        Text(
            if (listo) "¡PDF listo!" else "Creando tu PDF…",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextoPrincipal,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            when {
                listo -> "Abriendo tus documentos"
                totalPaginas == 1 -> "Uniendo 1 página"
                else -> "Uniendo $totalPaginas páginas"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colorTextoSuave,
        )
        Spacer(Modifier.height(24.dp))
        val modificadorBarra = Modifier.width(180.dp)
        val fondoBarra = Color.White.copy(alpha = 0.6f)
        if (listo) {
            LinearProgressIndicator(
                progress = { 1f },
                modifier = modificadorBarra,
                color = AzulBotonOscuro,
                trackColor = fondoBarra,
                strokeCap = StrokeCap.Round,
                drawStopIndicator = {},
            )
        } else {
            LinearProgressIndicator(
                modifier = modificadorBarra,
                color = AzulBotonOscuro,
                trackColor = fondoBarra,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}
