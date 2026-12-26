package com.fabio.escanerpdf.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fabio.escanerpdf.R
import com.fabio.escanerpdf.datos.CarpetaPdf
import com.fabio.escanerpdf.datos.ColorCarpeta
import com.fabio.escanerpdf.datos.DocumentoPdf
import com.fabio.escanerpdf.datos.OrganizadorCarpetas
import com.fabio.escanerpdf.ui.theme.AzulBotonOscuro
import com.fabio.escanerpdf.ui.theme.TextoPrincipal
import kotlinx.coroutines.launch

internal sealed interface PedidoNombre {
    data class Nueva(val documentoParaMover: DocumentoPdf?) : PedidoNombre
    data class Renombrar(val carpeta: CarpetaPdf) : PedidoNombre
}

@Composable
internal fun DialogoNombreCarpeta(pedido: PedidoNombre, alConfirmar: (String) -> Unit, alCancelar: () -> Unit) {
    val inicial = (pedido as? PedidoNombre.Renombrar)?.carpeta?.nombre.orEmpty()
    var nombre by remember { mutableStateOf(TextFieldValue(inicial, TextRange(0, inicial.length))) }
    val enfoque = remember { FocusRequester() }
    LaunchedEffect(Unit) { enfoque.requestFocus() }
    val valido = nombre.text.isNotBlank()

    AlertDialog(
        onDismissRequest = alCancelar,
        title = {
            Text(
                when (pedido) {
                    is PedidoNombre.Nueva -> "Nueva carpeta"
                    is PedidoNombre.Renombrar -> "Renombrar carpeta"
                },
            )
        },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { if (it.text.length <= OrganizadorCarpetas.LARGO_MAXIMO_NOMBRE) nombre = it },
                label = { Text("Nombre de la carpeta") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (valido) alConfirmar(nombre.text) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(enfoque),
            )
        },
        confirmButton = {
            TextButton(onClick = { alConfirmar(nombre.text) }, enabled = valido) {
                Text(if (pedido is PedidoNombre.Nueva) "Crear" else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = alCancelar) { Text("Cancelar") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PanelMoverACarpeta(
    documento: DocumentoPdf,
    carpetas: List<CarpetaPdf>,
    carpetaActual: String?,
    alElegir: (String?) -> Unit,
    alNuevaCarpeta: () -> Unit,
    alCerrar: () -> Unit,
) {
    val estado = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()

    fun cerrarY(accion: () -> Unit) {
        alcance.launch { estado.hide() }.invokeOnCompletion { accion() }
    }

    ModalBottomSheet(onDismissRequest = alCerrar, sheetState = estado, containerColor = Color.White) {
        Text(
            "Mover \"${documento.nombre}\" a…",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        LazyColumn {
            item {
                FilaPanel(R.drawable.ic_carpeta_nueva, "Nueva carpeta", null) { cerrarY(alNuevaCarpeta) }
            }
            if (carpetaActual != null) {
                item {
                    FilaPanel(R.drawable.ic_inicio, "Inicio", "Sacar de la carpeta") { cerrarY { alElegir(null) } }
                }
            }
            items(carpetas.filter { it.nombre != carpetaActual }, key = { it.nombre }) { carpeta ->
                FilaPanel(R.drawable.ic_carpeta, carpeta.nombre, textoCantidad(carpeta.cantidadPdfs)) {
                    cerrarY { alElegir(carpeta.nombre) }
                }
            }
        }
    }
}

@Composable
private fun FilaPanel(icono: Int, titulo: String, detalle: String?, alTocar: () -> Unit) {
    ListItem(
        headlineContent = { Text(titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = detalle?.let { texto -> { Text(texto) } },
        leadingContent = { Icon(painterResource(icono), contentDescription = null, tint = AzulBotonOscuro) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier
            .clickable(onClick = alTocar)
            .padding(horizontal = 8.dp),
    )
}

@Composable
internal fun DialogoBorrarCarpeta(carpeta: CarpetaPdf, alConfirmar: () -> Unit, alCancelar: () -> Unit) {
    val contenido = when (carpeta.cantidadPdfs) {
        0 -> "La carpeta \"${carpeta.nombre}\" está vacía y se borrará."
        1 -> "Se borrarán la carpeta \"${carpeta.nombre}\" y el PDF que tiene adentro."
        else -> "Se borrarán la carpeta \"${carpeta.nombre}\" y los ${carpeta.cantidadPdfs} PDF que tiene adentro."
    }
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text("¿Borrar la carpeta?") },
        text = { Text("$contenido Las copias que hayas guardado en Descargas no se borran.") },
        confirmButton = {
            TextButton(onClick = alConfirmar) { Text("Borrar") }
        },
        dismissButton = {
            TextButton(onClick = alCancelar) { Text("Cancelar") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PanelColorCarpeta(carpeta: CarpetaPdf, alElegir: (ColorCarpeta) -> Unit, alCerrar: () -> Unit) {
    val estado = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()

    ModalBottomSheet(onDismissRequest = alCerrar, sheetState = estado, containerColor = Color.White) {
        Text(
            "Color de \"${carpeta.nombre}\"",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ColorCarpeta.entries.forEach { color ->
                OpcionColor(color, elegido = color == carpeta.color) {
                    alcance.launch { estado.hide() }.invokeOnCompletion { alElegir(color) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun OpcionColor(color: ColorCarpeta, elegido: Boolean, alTocar: () -> Unit) {
    Column(
        modifier = Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(12.dp))
            .selectable(selected = elegido, role = Role.RadioButton, onClick = alTocar)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .border(if (elegido) 3.dp else 0.dp, if (elegido) TextoPrincipal else Color.Transparent, CircleShape)
                .padding(if (elegido) 5.dp else 0.dp)
                .background(Brush.linearGradient(color.tonos), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (elegido) {
                Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = Color.White)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(color.etiqueta, style = MaterialTheme.typography.labelMedium, color = TextoPrincipal)
    }
}
