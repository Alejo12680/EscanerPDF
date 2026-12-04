package com.fabio.escanerpdf.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.ui.theme.AzulBotonClaro
import com.fabio.escanerpdf.ui.theme.AzulBotonMedio
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.AzulCristalClaro
import com.fabio.escanerpdf.ui.theme.AzulCristalMedio
import com.fabio.escanerpdf.ui.theme.AzulCristalOscuro
import com.fabio.escanerpdf.ui.theme.AzulSuaveBorde
import com.fabio.escanerpdf.ui.theme.AzulSuaveClaro
import com.fabio.escanerpdf.ui.theme.AzulSuaveOscuro

val DegradadoBoton = Brush.verticalGradient(listOf(AzulBotonClaro, AzulBotonMedio, AzulBotonOscuro))
private val DegradadoSuave = Brush.verticalGradient(listOf(AzulSuaveClaro, AzulSuaveOscuro))
private val DegradadoCristal = Brush.verticalGradient(listOf(AzulCristalClaro, AzulCristalMedio, AzulCristalOscuro))

@Composable
fun BotonDegradado(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    elevacion: Dp = 6.dp,
    content: @Composable RowScope.() -> Unit,
) {
    BotonConFondo(
        onClick, modifier, enabled, DegradadoBoton, Color.White, elevacion, null,
        contentPadding, ButtonDefaults.MinHeight, content,
    )
}

@Composable
fun BotonSuave(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    BotonConFondo(
        onClick, modifier, enabled, DegradadoSuave, AzulBotonOscuro, 2.dp, BorderStroke(1.dp, AzulSuaveBorde),
        contentPadding, ButtonDefaults.MinHeight, content,
    )
}

@Composable
fun BotonCristal(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    BotonConFondo(
        onClick, modifier, true, DegradadoCristal, Color.White, 3.dp,
        BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
        PaddingValues(horizontal = 14.dp, vertical = 4.dp), 32.dp, content,
    )
}

@Composable
private fun BotonConFondo(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    fondo: Brush,
    colorContenido: Color,
    elevacion: Dp,
    borde: BorderStroke?,
    contentPadding: PaddingValues,
    altoMinimo: Dp,
    content: @Composable RowScope.() -> Unit,
) {
    val conBorde = if (borde != null) Modifier.border(borde, CircleShape) else Modifier
    CompositionLocalProvider(LocalContentColor provides colorContenido) {
        ProvideTextStyle(MaterialTheme.typography.labelLarge) {
            Row(
                modifier = modifier
                    .minimumInteractiveComponentSize()
                    .alpha(if (enabled) 1f else 0.5f)
                    .shadow(if (enabled) elevacion else 0.dp, CircleShape, spotColor = AzulBotonOscuro)
                    .clip(CircleShape)
                    .background(fondo)
                    .then(conBorde)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                    .defaultMinSize(minWidth = ButtonDefaults.MinWidth, minHeight = altoMinimo)
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
