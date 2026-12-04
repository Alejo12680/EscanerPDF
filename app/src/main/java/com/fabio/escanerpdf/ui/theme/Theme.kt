package com.fabio.escanerpdf.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colores = lightColorScheme(
    primary = AzulBotonOscuro,
    onPrimary = Color.White,
    primaryContainer = AzulBotonOscuro,
    onPrimaryContainer = Color.White,
    secondaryContainer = AzulSuaveOscuro,
    onSecondaryContainer = AzulBotonOscuro,
    background = Color.White,
    onBackground = TextoPrincipal,
    surface = Color.White,
    onSurface = TextoPrincipal,
    surfaceVariant = Color(0xFFEEF2F7),
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF3F6FA),
    surfaceContainerHigh = Color(0xFFEEF2F7),
    surfaceContainerHighest = Color(0xFFE8EDF3),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFE2E8F0),
)

@Composable
fun EscanerPDFTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colores,
        typography = Typography,
        content = content
    )
}
