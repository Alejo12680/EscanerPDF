package com.fabio.escanerpdf.ui.componentes

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.PistaDeslizador
import com.fabio.escanerpdf.ui.theme.TextoPrincipal
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val ALTO_PISTA = 64.dp
private val MARGEN_PERILLA = 5.dp
private val LADO_PERILLA = ALTO_PISTA - MARGEN_PERILLA * 2
private const val FRACCION_PARA_COMPLETAR = 0.8f

@Composable
fun DeslizarParaEscanear(alCompletar: () -> Unit, modifier: Modifier = Modifier) {
    val alCompletarActual by rememberUpdatedState(alCompletar)
    val vibracion = LocalHapticFeedback.current
    var desplazamiento by remember { mutableFloatStateOf(0f) }

    val pulso = rememberInfiniteTransition(label = "pulso")
    val brillo by pulso.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 900), RepeatMode.Reverse),
        label = "brillo",
    )

    BoxWithConstraints(
        modifier = modifier
            .height(ALTO_PISTA)
            .shadow(4.dp, CircleShape, spotColor = AzulBotonOscuro)
            .background(PistaDeslizador, CircleShape)
            .semantics {
                role = Role.Button
                onClick(label = "Escanear") {
                    alCompletarActual()
                    true
                }
            }
            .padding(MARGEN_PERILLA),
        contentAlignment = Alignment.CenterStart,
    ) {
        val maximo = with(LocalDensity.current) { (maxWidth - LADO_PERILLA).toPx() }.coerceAtLeast(0f)
        val avance = if (maximo > 0f) desplazamiento / maximo else 0f

        Text(
            "Desliza para escanear",
            modifier = Modifier.fillMaxWidth().padding(start = LADO_PERILLA),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = TextoPrincipal.copy(alpha = brillo * (1f - avance)),
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(desplazamiento.roundToInt(), 0) }
                .size(LADO_PERILLA)
                .shadow(6.dp, CircleShape, spotColor = AzulBotonOscuro)
                .background(DegradadoTarjeta, CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        desplazamiento = (desplazamiento + delta).coerceIn(0f, maximo)
                    },
                    onDragStopped = {
                        val completo = desplazamiento >= maximo * FRACCION_PARA_COMPLETAR
                        animate(desplazamiento, if (completo) maximo else 0f) { valor, _ -> desplazamiento = valor }
                        if (completo) {
                            vibracion.performHapticFeedback(HapticFeedbackType.LongPress)
                            alCompletarActual()
                            delay(1000)
                            desplazamiento = 0f
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_camara), contentDescription = null, tint = Color.White)
        }
    }
}
